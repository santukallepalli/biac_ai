import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclegatepassComponent } from './vehiclegatepass.component';

describe('VehiclegatepassComponent', () => {
  let component: VehiclegatepassComponent;
  let fixture: ComponentFixture<VehiclegatepassComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclegatepassComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclegatepassComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
