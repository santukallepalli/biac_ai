import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassgenerationComponent } from './passgeneration.component';

describe('PassgenerationComponent', () => {
  let component: PassgenerationComponent;
  let fixture: ComponentFixture<PassgenerationComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassgenerationComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassgenerationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
