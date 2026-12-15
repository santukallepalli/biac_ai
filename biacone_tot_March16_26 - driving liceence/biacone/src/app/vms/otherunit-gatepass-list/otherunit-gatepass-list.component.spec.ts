import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OtherunitGatepassListComponent } from './otherunit-gatepass-list.component';

describe('OtherunitGatepassListComponent', () => {
  let component: OtherunitGatepassListComponent;
  let fixture: ComponentFixture<OtherunitGatepassListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OtherunitGatepassListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OtherunitGatepassListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
