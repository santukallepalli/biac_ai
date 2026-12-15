import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MainScannerComponent } from './main-scanner.component';

describe('MainScannerComponent', () => {
  let component: MainScannerComponent;
  let fixture: ComponentFixture<MainScannerComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MainScannerComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MainScannerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
