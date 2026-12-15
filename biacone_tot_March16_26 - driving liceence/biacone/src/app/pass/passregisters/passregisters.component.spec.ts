import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassregistersComponent } from './passregisters.component';

describe('PassregistersComponent', () => {
  let component: PassregistersComponent;
  let fixture: ComponentFixture<PassregistersComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassregistersComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassregistersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
